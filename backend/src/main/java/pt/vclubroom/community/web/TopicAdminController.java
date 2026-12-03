package pt.vclubroom.community.web;

import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pt.vclubroom.community.application.TopicAdminService;
import pt.vclubroom.community.application.TopicAdminService.AdminTopicView;

/** /api/admin/community/topics (E32-S01): the security chain lets only admins in. */
@RestController
class TopicAdminController {

    record TopicRequest(String name, String description, Integer position, Boolean archived) { }

    private final TopicAdminService topics;

    private final pt.vclubroom.audit.api.AuditTrail audit;

    TopicAdminController(TopicAdminService topics, pt.vclubroom.audit.api.AuditTrail audit) {
        this.topics = topics;
        this.audit = audit;
    }

    @GetMapping("/api/admin/community/topics")
    List<AdminTopicView> adminCommunityTopics() {
        return topics.all();
    }

    @PostMapping("/api/admin/community/topics")
    @ResponseStatus(HttpStatus.CREATED)
    @org.springframework.transaction.annotation.Transactional
    AdminTopicView createCommunityTopic(@org.springframework.security.core.annotation.AuthenticationPrincipal
                                        pt.vclubroom.shared.security.AuthenticatedUser me, @RequestBody TopicRequest request) {
        AdminTopicView topic = topics.create(request.name(), request.description());
        audit.record(me.userId(), "COMMUNITY_TOPIC_CREATED", "COMMUNITY_TOPIC", topic.id(), topic.name());           // E35
        return topic;
    }

    @PatchMapping("/api/admin/community/topics/{topicId}")
    @org.springframework.transaction.annotation.Transactional
    AdminTopicView updateCommunityTopic(@org.springframework.security.core.annotation.AuthenticationPrincipal
                                        pt.vclubroom.shared.security.AuthenticatedUser me,
                                        @PathVariable("topicId") UUID topicId, @RequestBody TopicRequest request) {
        AdminTopicView topic = topics.update(topicId, request.name(), request.description(), request.position(), request.archived());
        audit.record(me.userId(), "COMMUNITY_TOPIC_UPDATED", "COMMUNITY_TOPIC", topicId.toString(), topic.name(),
            java.util.Map.of("archived", topic.archived()));
        return topic;
    }
}
