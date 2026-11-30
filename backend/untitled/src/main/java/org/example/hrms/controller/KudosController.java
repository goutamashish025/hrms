package org.example.hrms.controller;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.dto.KudosDTOs.*;
import org.example.hrms.exception.ResourceNotFoundException;
import org.example.hrms.model.User;
import org.example.hrms.repository.UserRepository;
import org.example.hrms.service.KudosService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/kudos")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class KudosController {

    private final KudosService kudosService;
    private final UserRepository userRepository;

    private User getLoggedInUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    @PostMapping("/send")
    public ResponseEntity<ApiResponse<KudoFeedItemDTO>> sendKudos(@RequestBody SendKudosRequestDTO dto) {
        User sender = getLoggedInUser();
        KudoFeedItemDTO res = kudosService.sendKudos(sender, dto);
        return ResponseEntity.ok(new ApiResponse<>("success", "Kudos sent successfully!", res));
    }

    @GetMapping("/feed")
    public ResponseEntity<ApiResponse<List<KudoFeedItemDTO>>> getFeed() {
        List<KudoFeedItemDTO> feed = kudosService.getKudosFeed();
        return ResponseEntity.ok(new ApiResponse<>("success", "Feed loaded", feed));
    }

    @PostMapping("/{kudoId}/like")
    public ResponseEntity<ApiResponse<KudoFeedItemDTO>> likeKudo(@PathVariable Long kudoId) {
        KudoFeedItemDTO res = kudosService.likeKudo(kudoId);
        return ResponseEntity.ok(new ApiResponse<>("success", "Liked!", res));
    }

    @GetMapping("/rewards")
    public ResponseEntity<ApiResponse<List<RewardItemDTO>>> getRewards() {
        List<RewardItemDTO> catalog = kudosService.getRewardCatalog();
        return ResponseEntity.ok(new ApiResponse<>("success", "Rewards catalog loaded", catalog));
    }

    @PostMapping("/redeem")
    public ResponseEntity<ApiResponse<String>> redeemItem(@RequestBody RedeemItemRequestDTO dto) {
        User user = getLoggedInUser();
        String code = kudosService.redeemItem(user, dto.getRewardItemId());
        return ResponseEntity.ok(new ApiResponse<>("success", "Item redeemed successfully! Code: " + code, code));
    }

    @GetMapping("/wallet")
    public ResponseEntity<ApiResponse<KudosWalletSummaryDTO>> getWallet() {
        User user = getLoggedInUser();
        KudosWalletSummaryDTO wallet = kudosService.getWalletSummary(user);
        return ResponseEntity.ok(new ApiResponse<>("success", "Wallet loaded", wallet));
    }

    @GetMapping("/leaderboard")
    public ResponseEntity<ApiResponse<List<LeaderboardUserDTO>>> getLeaderboard() {
        List<LeaderboardUserDTO> list = kudosService.getMonthlyLeaderboard();
        return ResponseEntity.ok(new ApiResponse<>("success", "Leaderboard loaded", list));
    }
}
