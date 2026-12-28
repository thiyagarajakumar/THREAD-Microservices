package com.thread.searchservice.dto;

public class PostEvent {

    private String eventType;
    private Long postId;
    private String title;
    private String content;
    private String postType;

    public PostEvent() {
    }

    public PostEvent(String eventType, Long postId,
                     String title, String content, String postType) {
        this.eventType = eventType;
        this.postId = postId;
        this.title = title;
        this.content = content;
        this.postType = postType;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public Long getPostId() {
        return postId;
    }

    public void setPostId(Long postId) {
        this.postId = postId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getPostType() {
        return postType;
    }

    public void setPostType(String postType) {
        this.postType = postType;
    }
}