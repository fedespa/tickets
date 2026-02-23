package com.ticket.app.modules.user.events;

public interface UserEventPublisher {

    void publishUserCreated(UserCreatedEvent event);

}
