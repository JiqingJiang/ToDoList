package org.example.todolist;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码加密测试工具
 * 用于生成BCrypt加密的密码
 */
public class PasswordEncoderTest {

    @Test
    public void generatePassword() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        // 生成一些常用密码的加密值
        System.out.println("admin123 -> " + encoder.encode("admin123"));
        System.out.println("123456 -> " + encoder.encode("123456"));
        System.out.println("password -> " + encoder.encode("password"));

        // 如果你知道之前注册时使用的明文密码，可以在这里加密
        String yourPassword = "17011010239Jjq@";  // 替换为你注册时使用的密码
        System.out.println(yourPassword + " -> " + encoder.encode(yourPassword));
    }

    @Test
    public void verifyPassword() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        // 测试密码验证
        String rawPassword = "admin123";
        String encodedPassword = "$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi";

        boolean matches = encoder.matches(rawPassword, encodedPassword);
        System.out.println("密码 '" + rawPassword + "' 验证结果: " + matches);
    }
}
