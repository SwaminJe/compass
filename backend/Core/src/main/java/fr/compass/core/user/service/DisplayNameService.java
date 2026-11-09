package fr.compass.core.user.service;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.GetUsersResult;
import com.google.firebase.auth.UidIdentifier;
import com.google.firebase.auth.UserIdentifier;
import com.google.firebase.auth.UserRecord;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Resolves the names shown next to reviews, threads and messages.
 * Anonymous content, and authors without a Firebase account or a name, show as {@link #ANONYMOUS}.
 */
@ApplicationScoped
public class DisplayNameService {

    public static final String ANONYMOUS = "Anonymous";

    // Firebase getUsers accepts at most 100 identifiers per call.
    private static final int FIREBASE_BATCH_SIZE = 100;

    /**
     * Looks up every uid with one Firebase call per 100 users, instead of one call per user.
     * Uids that cannot be resolved are left out of the map.
     */
    public Map<String, String> resolve(Collection<String> uids) {
        List<String> distinct = uids.stream().filter(Objects::nonNull).distinct().toList();
        Map<String, String> names = new HashMap<>();
        for (int start = 0; start < distinct.size(); start += FIREBASE_BATCH_SIZE) {
            List<UserIdentifier> chunk = distinct
                    .subList(start, Math.min(start + FIREBASE_BATCH_SIZE, distinct.size()))
                    .stream()
                    .<UserIdentifier>map(UidIdentifier::new)
                    .toList();
            try {
                GetUsersResult result = FirebaseAuth.getInstance().getUsers(chunk);
                for (UserRecord user : result.getUsers()) {
                    String name = user.getDisplayName();
                    if (name != null && !name.isBlank()) {
                        names.put(user.getUid(), name);
                    }
                }
            } catch (Exception e) {
                // Names are cosmetic: an unreachable Firebase must not fail the request.
            }
        }
        return names;
    }

    /** Name to display for one author, given names already fetched with {@link #resolve}. */
    public static String nameFor(Map<String, String> names, String uid, Boolean anonymous) {
        if (Boolean.TRUE.equals(anonymous) || uid == null) {
            return ANONYMOUS;
        }
        return names.getOrDefault(uid, ANONYMOUS);
    }

    /** Single lookup, for places that only ever show one author. */
    public String displayName(String uid, Boolean anonymous) {
        if (Boolean.TRUE.equals(anonymous) || uid == null) {
            return ANONYMOUS;
        }
        return nameFor(resolve(List.of(uid)), uid, false);
    }
}
