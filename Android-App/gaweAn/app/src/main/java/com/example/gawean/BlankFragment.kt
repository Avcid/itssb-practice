package com.example.gawean

import android.app.Activity
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.gawean.databinding.FragmentBlankBinding
import com.example.gawean.databinding.GaweanCardBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class BlankFragment : Fragment() {
    private lateinit var binding: FragmentBlankBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentBlankBinding.inflate(inflater)

        var location = ""

        binding.etSearchJob.doAfterTextChanged { text -> loadJobs(inflater, text.toString(), location) }

        binding.cgJobs.setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.isNotEmpty()) {
                when (checkedIds[0]) {
                    binding.chpAll.id -> {
                        location = ""
                        loadJobs(inflater, binding.etSearchJob.text.toString(), location)
                    }
                    binding.chpOnsite.id -> {
                        location = "Onsite"
                        loadJobs(inflater, binding.etSearchJob.text.toString(), location)
                    }
                    binding.chpRemote.id -> {
                        location = "Remote"
                        loadJobs(inflater, binding.etSearchJob.text.toString(), location)
                    }
                }
            }
        }

        loadJobs(inflater)

        return binding.root
    }

    private fun loadJobs(inflater: LayoutInflater, search: String = "", location: String = "") {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val encodedSearch = URLEncoder.encode(search, "UTF-8")
                val encodedLocation = URLEncoder.encode(location, "UTF-8")
                val url = "http://10.0.2.2:5000/api/jobs?search=$encodedSearch&location=$encodedLocation"
                val request = URL(url).openConnection() as HttpURLConnection
                request.requestMethod = "GET"

                val responseCode = request.responseCode
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val inputStream = request.inputStream.bufferedReader().use { it.readText() }
                    val convertJson = JSONObject(inputStream)
                    val getData = convertJson.getJSONArray("data")

                    lifecycleScope.launch(Dispatchers.Main) {
                        val adapter = object : RecyclerView.Adapter<GaweanViewHolder>() {
                            override fun onCreateViewHolder(
                                parent: ViewGroup,
                                viewType: Int
                            ): GaweanViewHolder {
                                val view = GaweanCardBinding.inflate(inflater, parent, false)
                                return GaweanViewHolder(view)
                            }

                            override fun onBindViewHolder(
                                holder: GaweanViewHolder,
                                position: Int
                            ) {
                                val job = getData.getJSONObject(position)
                                holder.binding.tvJobTitle.text = job.getString("name")
                                holder.binding.tvCompanyName.text = job.getJSONObject("company")
                                    .getString("name")

                                val shared = context?.getSharedPreferences("joblist", Activity.MODE_PRIVATE)
                                val savedList = JSONArray(shared?.getString("joblist", "[]"))
                                var isSaved = false
                                for (i in 0 until savedList.length()) {
                                    if (savedList.getJSONObject(i).getInt("id") == job.getInt("id")) {
                                        isSaved = true
                                        break
                                    }
                                }
                                holder.binding.btnSaveJob.isChecked = isSaved

                                holder.binding.btnSaveJob.setOnClickListener {
                                    val editor = shared?.edit()
                                    val dataJob = JSONArray(shared?.getString("joblist", "[]"))

                                    if (holder.binding.btnSaveJob.isChecked) {
                                        var alreadyExists = false
                                        for (i in 0 until dataJob.length()) {
                                            if (dataJob.getJSONObject(i).getInt("id") == job.getInt("id")) {
                                                alreadyExists = true
                                                break
                                            }
                                        }
                                        if (!alreadyExists) {
                                            dataJob.put(job)
                                        }
                                    } else {
                                        val updatedArray = JSONArray()
                                        for (i in 0 until dataJob.length()) {
                                            val item = dataJob.getJSONObject(i)
                                            if (item.getInt("id") != job.getInt("id")) {
                                                updatedArray.put(item)
                                            }
                                        }
                                        editor?.putString("joblist", updatedArray.toString())
                                        editor?.apply()
                                        return@setOnClickListener
                                    }

                                    editor?.putString("joblist", dataJob.toString())
                                    editor?.apply()
                                    shared?.getString("joblist", "[]")?.let { msg -> Log.d("Job Tersimpan", msg) }
                                }
                            }

                            override fun getItemCount(): Int {
                                return getData.length()
                            }
                        }

                        binding.rvExplore.adapter = adapter
                        binding.rvExplore.layoutManager =
                            LinearLayoutManager(this@BlankFragment.context)
                    }
                }
                request.disconnect()
            } catch (e: Exception) {
                Log.e("LoadJobsError", e.message.toString())
            }
        }
    }

    class GaweanViewHolder(val binding: GaweanCardBinding) : RecyclerView.ViewHolder(binding.root)
}