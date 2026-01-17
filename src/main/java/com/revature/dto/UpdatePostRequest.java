package com.revature.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.revature.model.Post.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public class UpdatePostRequest {

    private String title;
    private String subtitle;
    private String body;
    private PostStatus status;

    // Constructors
    public UpdatePostRequest() {
    }

    public UpdatePostRequest(String title, String subtitle, String body, PostStatus status) {
        this.title = title;
        this.subtitle = subtitle;
        this.body = body;
        this.status = status;
    }

    // Getters and Setters
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public PostStatus getStatus() {
        return status;
    }

    public void setStatus(PostStatus status) {
        this.status = status;
    }
}
