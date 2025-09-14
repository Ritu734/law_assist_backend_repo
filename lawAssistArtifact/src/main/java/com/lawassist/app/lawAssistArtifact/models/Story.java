package com.lawassist.app.lawAssistArtifact.models;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Story {
    private String title;
    private String description;
    private String image;

    @JsonProperty("ipc_section")
    private String source;

    private String url;

    // Getters and Setters (or use Lombok @Data if preferred)

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    @JsonProperty("source")
    public String getSource() { return source; }

    @JsonProperty("source")
    public void setSource(String source) { this.source = source; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
}
