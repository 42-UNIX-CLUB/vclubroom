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

    TopicAdminController(TopicAdminService topics) {
        this.topics = topics;
    }

    @GetMapping("/api/admin/community/topics")
    List<AdminTopicView> adminCommunityTopics() {
        return topics.all();
    }

    @PostMapping("/api/admin/community/topics")
    @ResponseStatus(HttpStatus.CREATED)
    AdminTopicView createCommunityTopic(@RequestBody TopicRequest request) {
        return topics.create(request.name(), request.description());
    }

    @PatchMapping("/api/admin/community/topics/{topicId}")
    AdminTopicView updateCommunityTopic(@PathVariable("topicId") UUID topicId, @RequestBody TopicRequest request) {
        return topics.update(topicId, request.name(), request.description(), request.position(), request.archived());
    }
}
