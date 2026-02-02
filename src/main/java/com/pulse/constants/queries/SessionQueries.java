package com.pulse.constants.queries;

public class SessionQueries {

    private SessionQueries() {}

    public static final String REVOKE_SESSION = """
            UPDATE pls_global.gt_user_session
            SET revoked = true
                token_version = token_version + 1
            WHERE id = :sessionId
            """;

    public static final String CONSUME_REFRESH_TOKEN = """
            UPDATE pls_global.gt_refresh_token
            set consumed_at = :consumedAt
                replaced_by = :replacedBy
            WHERE session_id = :sessionId
            AND consumed_at IS NULL
            """;

    public static final String CONSUME_REFRESH_TOKEN_BY_ID = """
            UPDATE pls_global.gt_refresh_token
            set consumed_at = :consumedAt
                replaced_by = :replacedBy
            WHERE id = :tokenId
            """;
}
