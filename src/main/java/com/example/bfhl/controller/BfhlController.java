package com.example.bfhl.controller;

import com.example.bfhl.service.AiService;
import com.example.bfhl.util.MathUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
public class BfhlController {

    @Value("${official.email}")
    private String email;

    private final AiService aiService;

    public BfhlController(AiService aiService) {
        this.aiService = aiService;
    }

    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of(
                "is_success", true,
                "official_email", email
        ));
    }

    @PostMapping("/bfhl")
    public ResponseEntity<?> bfhl(@RequestBody Map<String, Object> body) {

        if (body.size() != 1) {
            return ResponseEntity.badRequest().body(error("Exactly one key required"));
        }

        String key = body.keySet().iterator().next();
        Object value = body.get(key);
        Object data;

        switch (key) {

            case "fibonacci" -> {
                int n = (int) value;
                List<Integer> fib = new ArrayList<>();
                int a = 0, b = 1;
                for (int i = 0; i < n; i++) {
                    fib.add(a);
                    int c = a + b;
                    a = b;
                    b = c;
                }
                data = fib;
            }

            case "prime" -> {
                List<Integer> arr = (List<Integer>) value;
                data = arr.stream().filter(MathUtil::isPrime).toList();
            }

            case "lcm" -> {
                List<Integer> arr = (List<Integer>) value;
                int res = arr.get(0);
                for (int i = 1; i < arr.size(); i++)
                    res = MathUtil.lcm(res, arr.get(i));
                data = res;
            }

            case "hcf" -> {
                List<Integer> arr = (List<Integer>) value;
                int res = arr.get(0);
                for (int i = 1; i < arr.size(); i++)
                    res = MathUtil.gcd(res, arr.get(i));
                data = res;
            }

            case "AI" -> data = aiService.askAI(value.toString());

            default -> {
                return ResponseEntity.badRequest().body(error("Invalid key"));
            }
        }

        return ResponseEntity.ok(Map.of(
                "is_success", true,
                "official_email", email,
                "data", data
        ));
    }

    private Map<String, Object> error(String msg) {
        return Map.of(
                "is_success", false,
                "message", msg
        );
    }
}
