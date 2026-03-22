package com.reqwriteai.dto.writing;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record WritingRequest(
        @NotBlank(message = "Metin boş olamaz") @Size(min = 10, max = 5000, message = "Metin 10 ile 5000 karakter arasında olmalıdır") String text,

        String instruction, // Opsiyonel: "Daha resmi olsun", "Kısa olsun" vb.

        String language // "tr", "en" vb. (null ise otomatik algıla)
) {
}
