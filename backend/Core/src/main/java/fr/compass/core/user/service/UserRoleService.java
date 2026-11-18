package fr.compass.core.user.service;

import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.cloud.FirestoreClient;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@ApplicationScoped
public class UserRoleService {

    private static final String BANNED_ROLE = "banned";

    public Set<String> bannedAmong(Collection<String> uids) {
        List<String> distinct = uids.stream().filter(Objects::nonNull).distinct().toList();
        Set<String> banned = new HashSet<>();
        if (distinct.isEmpty()) {
            return banned;
        }
        try {
            Firestore db = FirestoreClient.getFirestore();
            DocumentReference[] refs = distinct.stream()
                    .map(uid -> db.collection("users").document(uid))
                    .toArray(DocumentReference[]::new);
            for (DocumentSnapshot doc : db.getAll(refs).get()) {
                if (doc.exists() && BANNED_ROLE.equals(doc.getString("role"))) {
                    banned.add(doc.getId());
                }
            }
        } catch (Exception e) {
            return new HashSet<>();
        }
        return banned;
    }
}
