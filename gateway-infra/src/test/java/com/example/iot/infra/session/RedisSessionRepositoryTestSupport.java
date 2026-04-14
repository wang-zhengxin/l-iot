package com.example.iot.infra.session;

final class RedisSessionRepositoryTestSupport {
    private RedisSessionRepositoryTestSupport() {
    }

    static RedisSessionRepository repository() {
        return new RedisSessionRepository();
    }
}
