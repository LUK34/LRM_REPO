package kw.kng.security.lrmApiSecurity.endpoint;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import kw.kng.security.lrmApiSecurity.config.LrmApiProperties;

@Service
public class LrmEndpointResolverImpl implements LrmEndpointResolver {

    private static final Logger log = LoggerFactory.getLogger(LrmEndpointResolverImpl.class);

    private final LrmApiProperties properties;
    private volatile String activeBaseUrl;

    public LrmEndpointResolverImpl(LrmApiProperties properties) {
        this.properties = properties;
    }

    @Override
    public List<String> getCandidateBaseUrls() {
        List<String> configured = properties.getCandidateBaseUrls();
        String active = activeBaseUrl;
        if (active == null) {
            return configured;
        }
        List<String> ordered = new ArrayList<>();
        ordered.add(active);
        for (String url : configured) {
            if (!active.equals(url)) {
                ordered.add(url);
            }
        }
        return ordered;
    }

    @Override
    public String getActiveBaseUrl() {
        return activeBaseUrl;
    }

    @Override
    public synchronized void markActive(String baseUrl) {
        if (baseUrl != null && !baseUrl.equals(activeBaseUrl)) {
            log.info("LRM API direct route marked active: {}", baseUrl);
        }
        this.activeBaseUrl = baseUrl;
    }

    @Override
    public synchronized void invalidate(String baseUrl) {
        if (baseUrl != null && baseUrl.equals(activeBaseUrl)) {
            log.warn("Invalidating active LRM API direct route: {}", activeBaseUrl);
            activeBaseUrl = null;
        }
    }

    @Override
    public synchronized void invalidate() {
        if (activeBaseUrl != null) {
            log.warn("Clearing active LRM API direct route: {}", activeBaseUrl);
        }
        activeBaseUrl = null;
    }
}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Implementation of LrmEndpointResolver (a Spring @Service singleton, shared by all threads).
 *
 * HOW IT WORKS
 *   - The active server is kept in memory only (field activeBaseUrl). After a restart the order starts
 *     again from server.prime.
 *   - getCandidateBaseUrls() puts the active server first, followed by the other configured servers.
 *
 * THREAD SAFETY (for senior developers)
 *   Many HTTP request threads use this one object at the same time.
 *   - "volatile" guarantees that a value written by one thread is immediately visible to the others,
 *     so reads (getActiveBaseUrl, getCandidateBaseUrls) need no lock.
 *   - "synchronized" on markActive / invalidate makes each check-then-change step atomic, so a thread
 *     cannot clear a server that another thread has just marked active between the check and the write.
 *   - getCandidateBaseUrls() copies the field into a local variable "active" first, so the method works
 *     with one consistent value even if another thread changes the field meanwhile.
 */
