package com.lms.service;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.multipart.MultipartFile;

@Service
public class SupabaseStorageService {

    private final WebClient webClient;

    @Value("${supabase.url}")
    private String supabaseUrl;

    @Value("${supabase.service-key}")
    private String serviceKey;

    @Value("${supabase.bucket}")
    private String bucket;

    public SupabaseStorageService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.build();
    }

    public String uploadFile(
            MultipartFile file,
            Long batchId) throws IOException {

        if (file.isEmpty()) {
            throw new RuntimeException("File cannot be empty");
        }

        String originalFileName = file.getOriginalFilename();

        if (originalFileName == null) {
            throw new RuntimeException("Invalid file name");
        }

        String lowerName =
                originalFileName.toLowerCase();

        if (!lowerName.endsWith(".pdf")
                && !lowerName.endsWith(".doc")
                && !lowerName.endsWith(".docx")
                && !lowerName.endsWith(".ppt")
                && !lowerName.endsWith(".pptx")) {

            throw new RuntimeException(
                    "Only PDF, DOC, DOCX, PPT and PPTX files are allowed"
            );
        }

        String fileName =
                UUID.randomUUID()
                + "-"
                + originalFileName;

        String filePath =
                "batch-" + batchId + "/" + fileName;

        String url =
                supabaseUrl
                + "/storage/v1/object/"
                + bucket
                + "/"
                + filePath;

        webClient.post()
                .uri(url)
                .header("apikey", serviceKey)
                .header(
                        "Authorization",
                        "Bearer " + serviceKey
                )
                .header(
                        HttpHeaders.CONTENT_TYPE,
                        file.getContentType()
                )
                .bodyValue(file.getBytes())
                .retrieve()
                .toBodilessEntity()
                .block();

        return filePath;
    }
    
    public String createSignedUrl(String filePath, int expiresIn)
    {

String url =
        supabaseUrl
        + "/storage/v1/object/sign/"
        + bucket
        + "/"
        + filePath;

Map<String, Object> body = new HashMap<>();

body.put("expiresIn", expiresIn);

Map<String, Object> response =
        webClient.post()
                .uri(url)
                .header("apikey", serviceKey)
                .header(
                        "Authorization",
                        "Bearer " + serviceKey
                )
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

if (response == null || !response.containsKey("signedURL")) {
    throw new RuntimeException(
            "Failed to generate signed URL"
    );
}

String signedPath =
        (String) response.get("signedURL");

return supabaseUrl
        + "/storage/v1"
        + signedPath;
}
    
    
    public String uploadAssignmentFile(
            MultipartFile file,
            Long assignmentId,
            Long studentId) throws IOException {

        if (file.isEmpty()) {
            throw new RuntimeException("File cannot be empty");
        }

        String originalFileName = file.getOriginalFilename();

        if (originalFileName == null) {
            throw new RuntimeException("Invalid file name");
        }

        String lowerName = originalFileName.toLowerCase();

        if (!lowerName.endsWith(".pdf")
                && !lowerName.endsWith(".doc")
                && !lowerName.endsWith(".docx")
                && !lowerName.endsWith(".ppt")
                && !lowerName.endsWith(".pptx")
                && !lowerName.endsWith(".zip")) {

            throw new RuntimeException(
                    "Only PDF, DOC, DOCX, PPT, PPTX and ZIP files are allowed"
            );
        }

        String fileName =
                UUID.randomUUID() + "-" + originalFileName;

        String filePath =
                "assignments/"
                + assignmentId
                + "/student-"
                + studentId
                + "/"
                + fileName;

        String url =
                supabaseUrl
                + "/storage/v1/object/"
                + bucket
                + "/"
                + filePath;

        webClient.post()
                .uri(url)
                .header("apikey", serviceKey)
                .header("Authorization", "Bearer " + serviceKey)
                .header(
                        HttpHeaders.CONTENT_TYPE,
                        file.getContentType()
                )
                .bodyValue(file.getBytes())
                .retrieve()
                .toBodilessEntity()
                .block();

        return filePath;
    }
}