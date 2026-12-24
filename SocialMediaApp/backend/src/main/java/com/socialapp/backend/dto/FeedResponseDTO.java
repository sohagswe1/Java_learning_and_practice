package com.socialapp.backend.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FeedResponseDTO {

    private List<PostResponseDTO> posts;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean last;
}
