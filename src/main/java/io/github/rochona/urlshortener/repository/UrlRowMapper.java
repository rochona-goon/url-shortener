package io.github.rochona.urlshortener.repository;

import io.github.rochona.urlshortener.model.Url;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public class UrlRowMapper implements RowMapper<Url> {
    @Override
    public Url mapRow(ResultSet rs, int rowNum) throws SQLException {

        Url url = new Url();

        url.setId(rs.getLong("id"));
        url.setOriginalUrl(rs.getString("original_url"));
        url.setShortCode(rs.getString("short_code"));
        url.setCreatedAt(rs.getTimestamp("created_at").toInstant());

        Timestamp timestamp = rs.getTimestamp("expires_at");
        url.setExpiresAt(timestamp != null ? timestamp.toInstant(): null);

        url.setRedirectCount(rs.getInt("redirect_count"));


        return url;
    }
}
