package com.sky.controller.token;

import com.sky.constant.JwtClaimsConstant;
import com.sky.properties.JwtProperties;
import com.sky.result.Result;
import com.sky.utils.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/token")
public class TokenController {

    @Autowired
    private JwtProperties jwtProperties;

    /**
     * 批量生成用户端Token用来压测
     *
     * @return Token列表
     */
    @GetMapping(value = "/user/csv", produces = MediaType.TEXT_PLAIN_VALUE + ";charset=UTF-8")
    public String generateUserTokensCsv() {
        log.info("开始批量生成用户Token并导出CSV");

        List<String> tokens = new ArrayList<>();

        for (int i = 1; i <= 3000; i++) {
            Map<String, Object> claims = new HashMap<>();
            claims.put(JwtClaimsConstant.USER_ID, (long) i);

            String token = JwtUtil.createJWT(
                    jwtProperties.getUserSecretKey(),
                    jwtProperties.getUserTtl(),
                    claims
            );

            tokens.add(token);
        }

        StringBuilder csvContent = new StringBuilder();
        csvContent.append("userId,token\n");
        for (int i = 0; i < tokens.size(); i++) {
            csvContent.append((i + 1)).append(",").append(tokens.get(i)).append("\n");
        }

        log.info("批量生成用户Token完成，共生成{}个", tokens.size());
        return csvContent.toString();
    }
}
