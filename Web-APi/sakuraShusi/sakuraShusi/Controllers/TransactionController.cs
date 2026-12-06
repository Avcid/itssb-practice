using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Http;
using Microsoft.AspNetCore.Mvc;
using sakuraShusi.Modols;
using System.Security.Claims;
using System.Security.Cryptography;

namespace sakuraShusi.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    public class TransactionController(SakuraSushiContext _context) : ControllerBase
    {
        private const string Letters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        private const string Digits = "0123456789";
        private const string AlphaNum = Letters + Digits;

        [Authorize(Roles = "Waiter,Cashier")]
        [HttpPost]
        public IActionResult newTrannsaction([FromForm] string tableNumber = "")
        {
            var userId = User.FindFirstValue(ClaimTypes.Sid);
            var convertGuid = Guid.TryParse(userId, out Guid convertedGuid);

            var checkTable = _context.Tables
                .FirstOrDefault(f => f.TableNumber == tableNumber);

            if (checkTable == null)
            {
                return NotFound(new { Message = "Table number not found!" });
            }

            var checkClosed = _context.Transactions.Any(f => f.ClosedAt == null && f.TableId == checkTable.Id);

            if (checkClosed)
            {
                return BadRequest(new { Message = "Table already has an open transaction" });
            }

            var newGuid = Guid.NewGuid();
            var uniqueCode = RandomCodeGenerator();

            if (_context.Transactions.Any(f => f.UniqueCode == uniqueCode))
            {
                uniqueCode = RandomCodeGenerator();
            }

            Transaction newTransaction = new Transaction
            {
                Id = newGuid,
                TableId = checkTable.Id,
                CashierId = convertedGuid,
                UniqueCode = uniqueCode,
                OpenedAt = DateTime.UtcNow,
                TotalAmount = 0
            };

            _context.Transactions.Add(newTransaction);
            _context.SaveChanges();

            return Ok(uniqueCode);
        }

        private string RandomCodeGenerator(int length = 4)
        {
            var random = new Random();
            var result = new char[length];

            result[0] = Letters[random.Next(Letters.Length)];
            result[1] = Digits[random.Next(Digits.Length)];

            for (int i = 2; i < length; i++)
            {
                result[i] = AlphaNum[random.Next(AlphaNum.Length)];
            }

            return new string(result);
        }
    }
}
