package io.github.rochona.urlshortener.repository;

import io.github.rochona.urlshortener.model.Url;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
public class UrlRepository {
    private final JdbcTemplate jdbcTemplate;

    public UrlRepository(JdbcTemplate jdbcTemplate){
        this.jdbcTemplate = jdbcTemplate;
    }

    public Url save(Url url){

        String sql = """
                insert into urls (original_url, short_code, expires_at)
                values (?, ?, ?)
                returning *
                """;
        Timestamp expiresAt =
                Timestamp.from(url.getExpiresAt());

        return jdbcTemplate.queryForObject(sql,
                new UrlRowMapper(),
                url.getOriginalUrl(),
                url.getShortCode(),
                expiresAt
        );
    }


    public Optional<Url> findByShortCode(String shortCode){

        String sql = """
                select * from urls
                where short_code = ?
                """;
        try{
            Url url = jdbcTemplate.queryForObject(sql,
                    new UrlRowMapper(), shortCode);

            return Optional.ofNullable(url);

        }catch (EmptyResultDataAccessException e){
            return Optional.empty();
        }

    }

    public Optional<Url> findByOriginalUrl(String originalUrl){

        String sql = """
                select * from urls
                where original_url = ?
                """;
        try{
            Url url = jdbcTemplate.queryForObject(sql,
                    new UrlRowMapper(), originalUrl);

            return Optional.ofNullable(url);

        }catch (EmptyResultDataAccessException e){
            return Optional.empty();
        }

    }

    public void incrementRedirectCount(long id){
        String sql = """
                update urls
                set redirect_count = redirect_count + 1
                where id = ?
                """;

        jdbcTemplate.update(sql, id);
    }

    public void deleteExpiredUrls(){
        String sql = """
                delete from urls
                where expires_at <= CURRENT_TIMESTAMP
                """;

        jdbcTemplate.update(sql);
    }
}
