package com.prestano.prova.dtos;

import java.util.List;

public class ResponseDTOs {
    public record AllUsersResponse(List<UserDTO> users, int count) {}

    public record ResponseWithMessage<T>(T data, String message) {}
}
