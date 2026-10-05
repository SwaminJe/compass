package fr.compass.core.forum.dto;

import java.util.List;

public record PagedModeratedForumMessageResponse(
        List<ModeratedForumMessageResponse> items,
        boolean hasNext
) {}