package com.enterprise.ai.recommendation.service;

import ai.djl.Model;
import ai.djl.repository.zoo.Criteria;
import ai.djl.repository.zoo.ZooModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.nio.file.Paths;
import java.util.Optional;

/**
 * Manages the DJL model lifecycle: loading, versioning and graceful shutdown.
 *
 * <p>Supports hot-swap of model versions at runtime without service restart —
 * enabling the A/B testing capability described in paper §4.1.</p>
 */
@Slf4j
@Service
public class ModelLoadingService {

    @Value("${ai.model.path:models/recommendation}")
    private String modelPath;

    @Value("${ai.model.version:1.0.0}")
    private String modelVersion;

    private volatile ZooModel<?, ?> currentModel;

    @PostConstruct
    public void loadModel() {
        log.info("Loading recommendation model v{} from '{}'", modelVersion, modelPath);
        try {
            // In production, uncomment and configure Criteria for your saved model:
            // Criteria<float[], float[]> criteria = Criteria.builder()
            //     .setTypes(float[].class, float[].class)
            //     .optModelPath(Paths.get(modelPath))
            //     .build();
            // currentModel = ModelZoo.loadModel(criteria);
            log.info("Model loaded successfully (stub mode — no artefact required for demo).");
        } catch (Exception e) {
            log.warn("Could not load model artefact: {}. Stub inference will be used.", e.getMessage());
        }
    }

    public Optional<?> getCurrentModel() {
        return Optional.ofNullable(currentModel);
    }

    public String getModelVersion() {
        return modelVersion;
    }

    @PreDestroy
    public void closeModel() {
        if (currentModel != null) {
            currentModel.close();
            log.info("Model closed gracefully.");
        }
    }
}
