package com.example.demo001.api;

import com.example.demo001.entity.Message;
import com.example.demo001.entity.Product;
import com.example.demo001.entity.User;
import com.example.demo001.service.MessageService;
import com.example.demo001.service.NotificationService;
import com.example.demo001.service.ProductService;
import com.example.demo001.service.UserService;
import com.example.demo001.vo.ConversationVO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/messages")
public class ApiMessageController {

    private final MessageService messageService;
    private final UserService userService;
    private final ProductService productService;
    private final NotificationService notificationService;

    public ApiMessageController(MessageService messageService,
                                UserService userService,
                                ProductService productService,
                                NotificationService notificationService) {
        this.messageService = messageService;
        this.userService = userService;
        this.productService = productService;
        this.notificationService = notificationService;
    }

    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Long>> unreadCount(HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }
        return ResponseEntity.ok(ApiResponse.ok(messageService.countUnread(user.getId())));
    }

    @GetMapping("/conversations")
    public ResponseEntity<ApiResponse<List<ConversationResponse>>> conversations(HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }
        List<ConversationResponse> result = messageService.getConversations(user.getId()).stream()
                .map(ConversationResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping("/chat/{otherUserId}")
    public ResponseEntity<ApiResponse<ChatResponse>> chat(@PathVariable Long otherUserId,
                                                          @RequestParam(required = false) Long productId,
                                                          HttpSession session) {
        User current = ApiSessionSupport.currentUser(session);
        if (current == null) {
            return ApiSessionSupport.unauthorized();
        }
        User other = userService.getUserById(otherUserId);
        if (other == null) {
            return ResponseEntity.badRequest().body(ApiResponse.error("other user not found"));
        }

        List<MessageResponse> messages = messageService.getMessagesBetween(current.getId(), otherUserId, productId)
                .stream()
                .map(MessageResponse::from)
                .toList();
        messageService.markConversationRead(current.getId(), otherUserId);

        ApiProductController.ProductDetailResponse product = null;
        if (productId != null) {
            Product found = productService.getDetail(productId);
            if (found != null) {
                product = ApiProductController.ProductDetailResponse.from(found, null, List.of());
            }
        }

        ChatResponse response = new ChatResponse(
                ApiAuthController.UserResponse.from(other),
                product,
                messages
        );
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<MessageResponse>> send(@RequestBody SendMessageRequest request,
                                                             HttpSession session) {
        User current = ApiSessionSupport.currentUser(session);
        if (current == null) {
            return ApiSessionSupport.unauthorized();
        }
        if (request.toUserId() == null || request.content() == null || request.content().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("toUserId and content are required"));
        }

        Message message = new Message();
        message.setFromUserId(current.getId());
        message.setToUserId(request.toUserId());
        message.setProductId(request.productId());
        message.setContent(request.content().trim());

        if (!messageService.sendMessage(message)) {
            return ResponseEntity.badRequest().body(ApiResponse.error("message send failed"));
        }
        notificationService.notifyUser(
                request.toUserId(),
                "message",
                "收到一条新消息",
                current.getUsername() + "：" + abbreviate(message.getContent(), 30),
                current.getId()
        );
        return ResponseEntity.ok(ApiResponse.ok("message sent", MessageResponse.from(message)));
    }

    private static String abbreviate(String content, int maxLength) {
        if (content == null || content.length() <= maxLength) {
            return content;
        }
        return content.substring(0, maxLength) + "...";
    }

    public record SendMessageRequest(Long toUserId, Long productId, String content) {
    }

    public record ChatResponse(
            ApiAuthController.UserResponse otherUser,
            ApiProductController.ProductDetailResponse product,
            List<MessageResponse> messages
    ) {
    }

    public record ConversationResponse(
            Long otherUserId,
            String otherUserName,
            String otherUserAvatar,
            String lastMessage,
            LocalDateTime lastTime,
            Long unreadCount,
            Long productId,
            String productTitle
    ) {
        public static ConversationResponse from(ConversationVO conversation) {
            return new ConversationResponse(
                    conversation.getOtherUserId(),
                    conversation.getOtherUserName(),
                    conversation.getOtherUserAvatar(),
                    conversation.getLastMessage(),
                    conversation.getLastTime(),
                    conversation.getUnreadCount(),
                    conversation.getProductId(),
                    conversation.getProductTitle()
            );
        }
    }

    public record MessageResponse(
            Long id,
            Long fromUserId,
            Long toUserId,
            Long productId,
            String content,
            Integer isRead,
            LocalDateTime createTime
    ) {
        public static MessageResponse from(Message message) {
            return new MessageResponse(
                    message.getId(),
                    message.getFromUserId(),
                    message.getToUserId(),
                    message.getProductId(),
                    message.getContent(),
                    message.getIsRead(),
                    message.getCreateTime()
            );
        }
    }
}
