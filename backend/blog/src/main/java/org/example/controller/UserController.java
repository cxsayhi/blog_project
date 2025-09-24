package org.example.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.DTO.LikeReturn;
import org.example.DTO.RegisterRequest;
import org.example.entity.R;
import org.example.enumerate.Renum;
import org.example.pojo.User;
import org.example.service.OSSService;
import org.example.service.UserService;
import org.example.utils.JwtUtil;
import org.example.utils.Md5Util;
import org.example.utils.RUtils;
import org.example.utils.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/user")
@Slf4j
public class UserController {
    @Autowired
    UserService userService;
    @Autowired
    StringRedisTemplate stringRedisTemplate;
    @Autowired
    private OSSService ossService;
    @Autowired
    private AuthenticationManager authenticationManager; // 注入 AuthenticationManager

    @Autowired
    private JwtUtil jwtUtil; // 注入 JwtUtil

    //register
    @PostMapping("/register")
    public R Register(@RequestBody RegisterRequest registerRequest) {
        if(registerRequest.getRePassword() == null || registerRequest.getPassword() == null || registerRequest.getUsername() == null || registerRequest.getEmail() == null) {
            return RUtils.Err(Renum.DATA_IS_NULL.getCode(), "请输入完整信息");
        }
        if(!registerRequest.getPassword().equals(registerRequest.getRePassword())) {
            return RUtils.Err(Renum.UNKNOWN_ERROR.getCode(), "请确保两次输入密码相同");
        }
        if(registerRequest.getUsername().length() > 50) {
            return RUtils.Err(Renum.UNKNOWN_ERROR.getCode(), "用户名太长");
        }
        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setEmail(registerRequest.getEmail());
        if(userService.findUserByEmail(user.getEmail()) != null) {
            return RUtils.Err(Renum.USER_IS_EXISTS.getCode(), "用户已存在,请更换注册邮箱");
        }
        user.setPassword(Md5Util.getMD5String(registerRequest.getPassword()));
        userService.addUser(user);
        return RUtils.success();
    }
    //login
//    @PostMapping("/login")
//    public R<String> login(@RequestBody User user){
//        User tempUser = userService.findUserByEmail(user.getEmail());
//        if(tempUser == null) {
//            return RUtils.Err(Renum.USER_NOT_EXIST.getCode(), "邮箱或密码错误");
//        }
//        if(Md5Util.getMD5String(user.getPassword()).equals(tempUser.getPassword())) {
//            Map<String, Object> claims = new HashMap<>();
//            claims.put("id", tempUser.getId());
//            claims.put("username", tempUser.getUsername());
//            String token = JwtUtil.genToken(claims);
//            ValueOperations<String, String> operations = stringRedisTemplate.opsForValue();
//            operations.set(token,token,12, TimeUnit.HOURS);
//            return RUtils.success(token);
//        } else {
//            return RUtils.Err(Renum.USER_NOT_EXIST.getCode(), "邮箱或密码错误");
//        }
//    }

    @PostMapping("/login")
    public R<String> login(@RequestBody User user) {
        try {
            // 1. 使用 AuthenticationManager 进行认证
            // AuthenticationManager 会调用 MyUserDetailsService 加载用户，并使用 PasswordEncoder 比对密码。
            // UsernamePasswordAuthenticationToken 封装了用户输入的 email (作为 principal) 和原始密码 (作为 credentials)。
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(user.getEmail(), user.getPassword())
            );

            // 2. 认证成功后，从 Authentication 对象中获取 UserDetails
            // authentication.getPrincipal() 返回的是 UserDetails 对象，实际上是我们的 SecurityUser 实例。
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();

            // 3. 根据 userDetails 中的 email (用户名) 从 UserService 获取完整的 User 实体信息
            // 这一步是必要的，因为 SecurityUser 中可能只包含认证所需的最少信息，
            // 而你可能需要 User 实体中的 id, username, role 等更多字段来生成 JWT claims。
            User tempUser = userService.findUserByEmail(userDetails.getUsername());

            // 理论上，如果认证成功，tempUser 不会为 null，但为了代码健壮性，可以保留此检查
            if (tempUser == null) {
                // 如果 Spring Security 认证成功但这里找不到用户，可能数据不一致，需要排查
                return RUtils.Err(Renum.UNKNOWN_ERROR.getCode(), "认证成功但用户数据异常");
            }

            // 4. 生成 JWT Token
            // 将用户的重要信息放入 claims，这些信息将在 JWT 中编码，便于后续访问时快速获取。
            Map<String, Object> claims = new HashMap<>();
            claims.put("id", tempUser.getId());
            claims.put("username", tempUser.getUsername());
            claims.put("email", tempUser.getEmail()); // 邮箱作为用户名，通常也会放入 JWT
            claims.put("role", tempUser.getRole()); // 用户角色信息，用于前端判断权限或直接在 JWT 中携带
            String token = jwtUtil.genToken(claims); // 使用 JwtUtil 生成 Token

            // 5. 将生成的 Token 存储到 Redis (用于白名单/黑名单机制)
            // 这里将 Token 本身作为 key，Token 本身作为 value，并设置与 JWT 相同的过期时间。
            // 这样，在 JWTAuthenticationFilter 中可以通过检查 Redis 中是否存在该 Token 来验证其有效性。
            ValueOperations<String, String> operations = stringRedisTemplate.opsForValue();
            operations.set(token, token, jwtUtil.expirationHours, TimeUnit.HOURS); // 使用 JwtUtil 中配置的过期时间

            // 6. 返回成功的响应，包含生成的 JWT Token
            return RUtils.success(token);
        } catch (BadCredentialsException e) {
            // 捕获 BadCredentialsException，这表示用户名或密码不正确
            return RUtils.Err(Renum.USER_NOT_EXIST.getCode(), "邮箱或密码错误");
        } catch (Exception e) {
            // 捕获其他任何在登录过程中可能发生的异常，并返回通用错误信息
            // 在实际项目中，这里可能需要更详细的日志记录
            System.err.println("登录过程中发生异常: " + e.getMessage()); // 打印异常信息到控制台
            return RUtils.Err(Renum.UNKNOWN_ERROR.getCode(), "登录失败，请稍后重试");
        }
    }
    //delete
    //logout
    @PostMapping("logout")
    public R logout(@RequestHeader("Authorization") String token){
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7); // 去掉 Bearer 前缀
        }
        ValueOperations<String, String> operations = stringRedisTemplate.opsForValue();
        if(operations.get(token)!=null) {
            operations.getAndDelete(token);
            return RUtils.success();
        } else {
            return RUtils.Err(Renum.USER_NOT_EXIST.getCode(), "已经退出");
        }
        }
    //edit username
    @PutMapping("editUsername")
    @Transactional
    public R editUsername(@RequestParam String username){
        if(username == null || username == "") {
            return RUtils.Err(Renum.DATA_IS_NULL.getCode(),"请输入合法参数");
        }
        try {
            userService.updateUsername(username);
        } catch (RuntimeException e) {
            log.error("更新信息出错" + e.getMessage(),e);
            return RUtils.Err(Renum.UNKNOWN_ERROR.getCode(), e.getMessage());
        }
        System.out.println();
        return RUtils.success();
    }
    //edit bio
    @PutMapping("editBio")
    public R editBio(String bio){
        try {
            userService.updateBio(bio);
        } catch (RuntimeException e) {
            log.error("更新信息出错" + e.getMessage(),e);
            return RUtils.Err(Renum.UNKNOWN_ERROR.getCode(), e.getMessage());
        }
        return RUtils.success();
    }
    //update Avatar
    @Transactional
    @PutMapping("editAvatar")
    public R editAvater(@RequestParam("file") MultipartFile file){
        try{
            //上传照片
            String avatarUrl = ossService.uploadAvatar(file);
            //添加照片到用户
            String url = userService.findAvatarById();
            userService.addAvatar(avatarUrl);
            // TODO：写入用户数据库
            //删除oss中原来的图片
            ossService.deleteFile(url);
            return RUtils.success(avatarUrl);
        } catch (Exception e) {
            return RUtils.Err(Renum.UNKNOWN_ERROR.getCode(), e.getMessage());
        }
    }
    //recover account
    //likeBlogs
    @Transactional
    @PostMapping("toggleLike")
    public R toggleLike(@RequestParam("blogId") Long blogId) {
        LikeReturn likeReturn;
        try {
            likeReturn = userService.findLike(blogId);
            if (likeReturn == null) {
                userService.addLike(blogId);
                userService.incrementLikeCount(blogId);
            } else {
                userService.unlike(blogId);
                userService.decrementLikeCount(blogId);
            }
        } catch (RuntimeException e) {
            return RUtils.Err(Renum.UNKNOWN_ERROR.getCode(), e.getMessage());
        }
        return RUtils.success();
    }
    @GetMapping("/getLike")
    public R<Boolean> getLike(@RequestParam("blogId") Long blogId) {
        Boolean like = userService.getLike(blogId);
        return RUtils.success(like);
    }
    //changePassword
    @PostMapping("/updatePwd")
    public R updatePwd(@RequestBody Map<String,String> params,@RequestHeader("Authorization") String token){
        String oldPwd = params.get("old_pwd");
        String newPwd = params.get("new_pwd");
        String rePwd = params.get("re_pwd");
        if(oldPwd.isEmpty()==true||newPwd.isEmpty()==true||rePwd.isEmpty()==true){
            return RUtils.Err(Renum.DATA_IS_NULL.getCode(), "缺少必要参数");
        }
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long id = ((Number) claims.get("id")).longValue();
        User user = userService.findUserById(id);
        String md5 =Md5Util.getMD5String(oldPwd);
        if(!user.getPassword().equals(md5)){
            return RUtils.Err(Renum.UNKNOWN_ERROR.getCode(), "原密码不正确");
        }
        if(!rePwd.equals(newPwd)){
            return RUtils.Err(Renum.UNKNOWN_ERROR.getCode(), "两次填写的新密码不一样");
        }
        userService.updatePassword(newPwd);
        ValueOperations<String, String> operations = stringRedisTemplate.opsForValue();
        operations.getOperations().delete(token);
        return  RUtils.success();
    }
    //getSelf
    @GetMapping("/getSelf")
    public R<User> getSelf(){
        User user = userService.getSelf();
        return RUtils.success(user);
    }
    //findUser
    @GetMapping("/searchUser")
    public R<List<User>> searchUser(@RequestParam String key){
        List<User> lists = userService.searchUser(key);
        if (lists.isEmpty()) {
            return RUtils.success("未查询到相关内容");
        }
        return RUtils.success(lists);
    }
    //get information of the user
    @GetMapping("/getUserById")
    public R<User> getUserById(@RequestParam("id") Long id){
        User user = userService.findUserById(id);
        return RUtils.success(user);
    }
    //register
    @PostMapping("/admin/register")
    public R AdminRegister(@RequestBody RegisterRequest registerRequest) {
        if(registerRequest.getRePassword() == null || registerRequest.getPassword() == null || registerRequest.getUsername() == null || registerRequest.getEmail() == null) {
            return RUtils.Err(Renum.DATA_IS_NULL.getCode(), "请输入完整信息");
        }
        if(!registerRequest.getPassword().equals(registerRequest.getRePassword())) {
            return RUtils.Err(Renum.UNKNOWN_ERROR.getCode(), "请确保两次输入密码相同");
        }
        if(registerRequest.getUsername().length() > 50) {
            return RUtils.Err(Renum.UNKNOWN_ERROR.getCode(), "用户名太长");
        }
        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setEmail(registerRequest.getEmail());
        if(userService.findUserByEmail(user.getEmail()) != null) {
            return RUtils.Err(Renum.USER_IS_EXISTS.getCode(), "用户已存在,请更换注册邮箱");
        }
        user.setPassword(Md5Util.getMD5String(registerRequest.getPassword()));
        userService.addAdmin(user);
        return RUtils.success();
    }

}
