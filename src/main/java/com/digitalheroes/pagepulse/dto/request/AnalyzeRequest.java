package com.digitalheroes.pagepulse.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.URL;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalyzeRequest {

    @NotBlank(message = "URL cannot be blank")
    @URL(message = "URL must be a valid HTTP or HTTPS web address")
    private String url;
}
