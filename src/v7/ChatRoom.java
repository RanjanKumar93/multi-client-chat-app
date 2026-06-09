package v7;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class ChatRoom {

    private final Set<Session> participants =
            Collections.synchronizedSet(
                    new HashSet<>());

    public void join(Session session) {

        participants.add(session);

        System.out.println(
                "Participant Joined. Total = "
                        + participants.size());
    }

    public void leave(Session session) {

        participants.remove(session);

        System.out.println(
                "Participant Left. Total = "
                        + participants.size());
    }

    public void broadcast(
            String message,
            Session sender) {

        synchronized (participants) {

            for (Session participant : participants) {

                if (participant != sender) {

                    try {

                        participant.send(message);

                    } catch (Exception e) {

                        e.printStackTrace();
                    }
                }
            }
        }
    }
}