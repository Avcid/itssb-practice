using System.ComponentModel.DataAnnotations;

namespace sakuraShusi.DTOs
{
    public class loginDTO
    {
        [Required]
        public string Username { get; set; } = null!;
        [Required]
        public string Password { get; set; } = null!;
    }
}
