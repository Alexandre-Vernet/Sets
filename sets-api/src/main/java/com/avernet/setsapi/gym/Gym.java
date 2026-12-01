package com.avernet.setsapi.gym;

import com.avernet.setsapi.user.User;

public record Gym(Long id, String name, Boolean active, User user) {
}
