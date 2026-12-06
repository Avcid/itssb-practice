using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Http;
using Microsoft.AspNetCore.Mvc;
using Microsoft.IdentityModel.Tokens;
using sakuraShusi.DTOs;
using sakuraShusi.Modols;
using System.IdentityModel.Tokens.Jwt;
using System.Security.Claims;
using System.Security.Cryptography;
using System.Text;

namespace sakuraShusi.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    public class AuthController(SakuraSushiContext _context) : ControllerBase
    {

        [HttpPost("SignIn")]
        public IActionResult login(loginDTO dto)
        {
            var pass = HashPassword(dto.Password);
            var user = _context.Users.FirstOrDefault(x => x.Username == dto.Username && x.PasswordHash == pass);
            if (user == null)
            {
                return Unauthorized();
            }

            var token = genJWT(user);

            return Ok(new
            {
                token = token,
                expireAt = DateTime.UtcNow.AddDays(1),
            });
        }

        [Authorize]
        [HttpGet("Me")]
        public IActionResult me()
        {
            var getId = User.FindFirst(ClaimTypes.NameIdentifier)?.Value;
            Guid.TryParse(getId, out var resultId);

            var user = _context.Users.FirstOrDefault(x => x.Id == resultId);
            if (user == null)
            {
                return NotFound();
            }

            return Ok(new
            {
                user.FullName,
                user.Username,
                user.Email,
                user.PhoneNumber,
                user.Role
            });
        }

        string HashPassword(string password)
        {
            var hashedBytes = SHA256.HashData(Encoding.UTF8.GetBytes(password));
            return BitConverter.ToString(hashedBytes).Replace("-", "").ToLower();
        }

        private string genJWT(User user)
        {
            var key = new SymmetricSecurityKey(Encoding.UTF8.GetBytes("sdjhfkjsdhfuewhuwueifjskfnnvmcxvnkjsdhfuiewyt8yshjcxnvmxbvnjkdshgiuryy38927528975"));
            var signCreds = new SigningCredentials(key, SecurityAlgorithms.HmacSha256);
            var expire = DateTime.UtcNow.AddDays(1);

            var claim = new List<Claim>
            {
                new Claim(ClaimTypes.NameIdentifier, user.Id.ToString()),
                new Claim(ClaimTypes.Role, user.Role),
                new Claim("FullName", user.FullName)
            };

            var token = new JwtSecurityToken(
                claims: claim,
                signingCredentials: signCreds,
                expires: expire
                );

            return new JwtSecurityTokenHandler().WriteToken(token);
        }
    }
}
