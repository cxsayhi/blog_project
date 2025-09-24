package org.example.security; // 你的包名，应与 PasswordEncoderConfig 中引用的一致

import org.example.utils.Md5Util; // 导入你现有的 Md5Util 工具类
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 自定义的 MD5PasswordEncoder 实现。
 * 用于兼容数据库中已使用 MD5 算法存储的密码。
 *
 * 警告：MD5 是一种弱哈希算法，容易受到彩虹表攻击和碰撞攻击。
 * 在生产环境中，强烈建议迁移到更安全的密码哈希算法，如 BCrypt 或 Argon2。
 * 此实现仅为临时兼容方案。
 */
public class MD5PasswordEncoder implements PasswordEncoder {

    /**
     * 对原始密码字符串进行 MD5 加密。
     * @param rawPassword 原始（未加密）密码
     * @return MD5 加密后的密码字符串
     */
    @Override
    public String encode(CharSequence rawPassword) {
        if (rawPassword == null) {
            return null; // 或者抛出 IllegalArgumentException，根据你的需求决定
        }
        return Md5Util.getMD5String(rawPassword.toString());
    }

    /**
     * 比较原始密码和数据库中已编码（MD5加密）的密码是否匹配。
     * @param rawPassword 原始（用户输入）密码
     * @param encodedPassword 数据库中存储的 MD5 加密后的密码
     * @return 如果原始密码经过 MD5 加密后与存储的密码匹配，则返回 true；否则返回 false。
     */
    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        if (rawPassword == null || encodedPassword == null) {
            return false;
        }
        // 使用 Md5Util 的 getMD5String 方法对原始密码进行加密，然后与 encodedPassword 进行比较
        String encodedRawPassword = Md5Util.getMD5String(rawPassword.toString());
        return encodedPassword.equals(encodedRawPassword);
    }
}
