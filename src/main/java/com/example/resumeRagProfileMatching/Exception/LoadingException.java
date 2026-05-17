package com.example.resumeRagProfileMatching.Exception;

import lombok.*;

@EqualsAndHashCode(callSuper = true)
@ToString
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoadingException extends RuntimeException{
    private String errorMessage;

}
