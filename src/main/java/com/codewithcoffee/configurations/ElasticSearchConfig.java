package com.codewithcoffee.configurations;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.elasticsearch.client.ClientConfiguration;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchConfiguration;
import org.springframework.data.elasticsearch.repository.config.EnableElasticsearchRepositories;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;
import java.io.FileInputStream;
import java.io.InputStream;
import java.security.KeyStore;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;

@Configuration
@EnableElasticsearchRepositories(basePackages = "com.codewithcoffee.repositories")
public class ElasticSearchConfig extends ElasticsearchConfiguration {

    @Value("${elasticsearch.username}")
    private String username;

    @Value("${elasticsearch.password}")
    private String password;

    @Override
    public ClientConfiguration clientConfiguration() {
        try {
            return ClientConfiguration.builder()
                    .connectedTo("localhost:9200")
                    .usingSsl(sslContext())
                    .withBasicAuth(username, password)
                    .build();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public SSLContext sslContext() throws Exception {

        // Parse an X.509 certificate
        CertificateFactory cf = CertificateFactory.getInstance("X.509");
        Certificate ca;

        // Generate certificate from the PEM.crt trxt file
        try (InputStream is = new FileInputStream("src/main/resources/http_ca.crt")) {
            ca = cf.generateCertificate(is);
        }

        // create truststore in-memory
        KeyStore trustStore = KeyStore.getInstance("pkcs12");
        trustStore.load(null, null);

        // Certificate entry in truststore with alias  "ca" we can refer letter using "ca"
        trustStore.setCertificateEntry("ca", ca);

        // Validates certificates in KeyStore
        TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        tmf.init(trustStore);

        // Wraps it all up to handle secure sockets
        SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(null, tmf.getTrustManagers(), null);

        return sslContext;
    }
}
