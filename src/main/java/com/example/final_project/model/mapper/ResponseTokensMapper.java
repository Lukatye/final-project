package com.example.final_project.model.mapper;


import com.example.final_project.model.dto.ResponseTokensDto;

public class ResponseTokensMapper {

    public static ResponseTokensDto toResponseTokensDto(String token, Long expiration) {
        return new ResponseTokensDto(token,expiration);
    }

}
