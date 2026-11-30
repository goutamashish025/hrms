package org.example.hrms.service;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.KudosDTOs.*;
import org.example.hrms.exception.ResourceNotFoundException;
import org.example.hrms.model.PeerKudo;
import org.example.hrms.model.RewardItem;
import org.example.hrms.model.RewardRedemption;
import org.example.hrms.model.User;
import org.example.hrms.repository.PeerKudoRepository;
import org.example.hrms.repository.RewardItemRepository;
import org.example.hrms.repository.RewardRedemptionRepository;
import org.example.hrms.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class KudosService {

    private final PeerKudoRepository kudoRepository;
    private final RewardItemRepository rewardItemRepository;
    private final RewardRedemptionRepository redemptionRepository;
    private final UserRepository userRepository;

    @Transactional
    public KudoFeedItemDTO sendKudos(User sender, SendKudosRequestDTO dto) {
        User receiver = userRepository.findById(dto.getReceiverId())
                .orElseThrow(() -> new ResourceNotFoundException("Receiver not found"));

        int pts = dto.getPoints() != null ? dto.getPoints() : 50;

        PeerKudo kudo = PeerKudo.builder()
                .sender(sender)
                .receiver(receiver)
                .badge(dto.getBadge())
                .message(dto.getMessage())
                .pointsAwarded(pts)
                .likesCount(0)
                .createdAt(LocalDateTime.now())
                .build();

        return toDTO(kudoRepository.save(kudo));
    }

    @Transactional(readOnly = true)
    public List<KudoFeedItemDTO> getKudosFeed() {
        return kudoRepository.findAllByOrderByCreatedAtDesc()
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional
    public KudoFeedItemDTO likeKudo(Long kudoId) {
        PeerKudo kudo = kudoRepository.findById(kudoId)
                .orElseThrow(() -> new ResourceNotFoundException("Kudo not found"));
        kudo.setLikesCount(kudo.getLikesCount() + 1);
        return toDTO(kudoRepository.save(kudo));
    }

    @Transactional
    public List<RewardItemDTO> getRewardCatalog() {
        List<RewardItem> items = rewardItemRepository.findByActiveTrue();
        if (items.isEmpty()) {
            items = seedDefaultRewards();
        }
        return items.stream().map(this::toRewardDTO).collect(Collectors.toList());
    }

    @Transactional
    public String redeemItem(User user, Long rewardItemId) {
        RewardItem item = rewardItemRepository.findById(rewardItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Reward item not found"));

        KudosWalletSummaryDTO wallet = getWalletSummary(user);
        if (wallet.getBalancePoints() < item.getCostPoints()) {
            throw new IllegalArgumentException("Insufficient reward coins. You need " + item.getCostPoints() + " points, but have " + wallet.getBalancePoints());
        }

        String code = "SWAG-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        RewardRedemption redemption = RewardRedemption.builder()
                .employee(user)
                .rewardItem(item)
                .pointsSpent(item.getCostPoints())
                .status("FULFILLED")
                .redemptionCode(code)
                .redeemedAt(LocalDateTime.now())
                .build();

        redemptionRepository.save(redemption);
        return code;
    }

    @Transactional(readOnly = true)
    public KudosWalletSummaryDTO getWalletSummary(User user) {
        int earned = kudoRepository.sumPointsByReceiver(user);
        int spent = redemptionRepository.sumPointsSpentByEmployee(user);
        int balance = Math.max(0, earned - spent);

        int received = kudoRepository.findByReceiverOrderByCreatedAtDesc(user).size();

        return KudosWalletSummaryDTO.builder()
                .balancePoints(balance)
                .totalPointsEarned(earned)
                .totalPointsSpent(spent)
                .kudosReceivedCount(received)
                .kudosGivenCount(0)
                .build();
    }

    @Transactional(readOnly = true)
    public List<LeaderboardUserDTO> getMonthlyLeaderboard() {
        List<PeerKudo> all = kudoRepository.findAll();
        Map<User, List<PeerKudo>> grouped = all.stream().collect(Collectors.groupingBy(PeerKudo::getReceiver));

        return grouped.entrySet().stream()
                .map(e -> {
                    User u = e.getKey();
                    List<PeerKudo> list = e.getValue();
                    int points = list.stream().mapToInt(PeerKudo::getPointsAwarded).sum();
                    String topBadge = list.stream()
                            .collect(Collectors.groupingBy(PeerKudo::getBadge, Collectors.counting()))
                            .entrySet().stream().max(Map.Entry.comparingByValue())
                            .map(Map.Entry::getKey).orElse("TEAM_PLAYER");

                    return LeaderboardUserDTO.builder()
                            .userId(u.getId())
                            .name(u.getFirstName() + " " + u.getLastName())
                            .code(u.getEmployeeCode())
                            .department(u.getDepartment())
                            .totalKudosReceived(list.size())
                            .totalPointsEarned(points)
                            .topBadge(topBadge)
                            .build();
                })
                .sorted((a, b) -> b.getTotalPointsEarned().compareTo(a.getTotalPointsEarned()))
                .limit(5)
                .collect(Collectors.toList());
    }

    private List<RewardItem> seedDefaultRewards() {
        List<RewardItem> list = new ArrayList<>();
        list.add(RewardItem.builder()
                .name("Official Engineered Hoodie (Navy Blue)")
                .category("SWAG")
                .costPoints(300)
                .icon("fa-shirt")
                .description("Premium cotton hoodie embroidered with company tech crest.")
                .stockQuantity(45)
                .active(true)
                .build());

        list.add(RewardItem.builder()
                .name("Amazon ₹1,500 Digital Gift Voucher")
                .category("VOUCHER")
                .costPoints(500)
                .icon("fa-gift")
                .description("Instant e-gift card redeemable on Amazon India for tech & essentials.")
                .stockQuantity(100)
                .active(true)
                .build());

        list.add(RewardItem.builder()
                .name("Paid Recharge & Wellness Day Off")
                .category("WELLNESS")
                .costPoints(1000)
                .icon("fa-spa")
                .description("1 bonus paid recharge day credited automatically into your leave ledger.")
                .stockQuantity(20)
                .active(true)
                .build());

        list.add(RewardItem.builder()
                .name("Sony WH-1000XM5 ANC Headphones")
                .category("TECH")
                .costPoints(2500)
                .icon("fa-headphones")
                .description("Industry-leading active noise-cancelling wireless headphones.")
                .stockQuantity(8)
                .active(true)
                .build());

        return rewardItemRepository.saveAll(list);
    }

    private KudoFeedItemDTO toDTO(PeerKudo k) {
        return KudoFeedItemDTO.builder()
                .id(k.getId())
                .senderId(k.getSender().getId())
                .senderName(k.getSender().getFirstName() + " " + k.getSender().getLastName())
                .senderCode(k.getSender().getEmployeeCode())
                .receiverId(k.getReceiver().getId())
                .receiverName(k.getReceiver().getFirstName() + " " + k.getReceiver().getLastName())
                .receiverCode(k.getReceiver().getEmployeeCode())
                .receiverDepartment(k.getReceiver().getDepartment())
                .badge(k.getBadge())
                .message(k.getMessage())
                .pointsAwarded(k.getPointsAwarded())
                .likesCount(k.getLikesCount())
                .createdAt(k.getCreatedAt())
                .build();
    }

    private RewardItemDTO toRewardDTO(RewardItem r) {
        return RewardItemDTO.builder()
                .id(r.getId())
                .name(r.getName())
                .category(r.getCategory())
                .costPoints(r.getCostPoints())
                .icon(r.getIcon())
                .description(r.getDescription())
                .stockQuantity(r.getStockQuantity())
                .active(r.getActive())
                .build();
    }
}
