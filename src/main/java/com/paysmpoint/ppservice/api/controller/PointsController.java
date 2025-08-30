package com.paysmpoint.ppservice.api.controller;

import com.paysmpoint.ppservice.service.PointsService;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.paysmpoint.ppservice.service.TokenPairGuard;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;

@Log4j2
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/pp/points")
public class PointsController {
    private final TokenPairGuard tokenGuard;
    private final PointsService pointsService; // 실제 포인트 비즈 로직 서비스 (조회/충전 등)

    /** 조회 */
    @GetMapping("/query")
    public ResponseEntity<?> query(@RequestHeader(value = "Authorization", required = false) String authz,
                                   @RequestHeader(value = "X-Refresh-Token", required = false) String refresh,
                                   HttpServletRequest request) {

        log.info("^^ query-token : {}, {}", authz, refresh);

        var ar = tokenGuard.authenticateOrRefresh(extractBearer(authz), refresh, request);


        if (!ar.isOk()) {
            return ResponseEntity.status(401).body(Status.only(ar.getFailReason()));
        }
        //long points = pointsService.getPoints(ar.getMemberIdx()); // 실제 구현
        long points = 10000;
        return ResponseEntity.ok(PointsResponse.ok(points, ar));

    }


    /** 충전 */
    @PostMapping("/charge")
    public ResponseEntity<?> charge(@RequestHeader(value = "Authorization", required = false) String authz,
                                    @RequestHeader(value = "X-Refresh-Token", required = false) String refresh,
                                    @RequestBody ChargeRequest req,
                                    HttpServletRequest request) {
        var ar = tokenGuard.authenticateOrRefresh(extractBearer(authz), refresh, request);
        if (!ar.isOk()) {
            return ResponseEntity.status(401).body(Status.only(ar.getFailReason()));
        }
        //long newPoints = pointsService.charge(ar.getMemberIdx(), req.getAmount()); // 실제 구현
        long newPoints = 20000;
        return ResponseEntity.ok(PointsResponse.ok(newPoints, ar));
    }



    private String extractBearer(String authz) {
        if (authz == null) return null;
        return authz.startsWith("Bearer ") ? authz.substring(7) : authz;
    }

    // ===== DTO =====
    @Data
    public static class ChargeRequest { private long amount; }

    @Data
    public static class Status {
        private String status;
        public static Status only(String s) { var r = new Status(); r.status = s; return r; }
    }

    @Data
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class PointsResponse {
        private String status;          // "OK"
        private long points;
        private String accessToken;     // 회전 시에만 포함
        private String refreshToken;    // 회전 시에만 포함
        public static PointsResponse ok(long points, TokenPairGuard.AuthResult ar) {
            var r = new PointsResponse();
            r.status = "OK";
            r.points = points;
            if (ar.isRotated()) {
                r.accessToken = ar.getNewAccessToken();
                r.refreshToken = ar.getNewRefreshToken();
            }
            return r;
        }
    }

}
