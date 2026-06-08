package com.saveyourtokens.config;

/** User-configurable settings. Serialised to JSON by AppConfigPersistence. */
public class AppConfig {

    private boolean ocrEnabled = false;
    private float outputDpi = 150f;
    private boolean includeImages = true;

    public boolean isOcrEnabled() {
        return ocrEnabled;
    }

    public void setOcrEnabled(boolean ocrEnabled) {
        this.ocrEnabled = ocrEnabled;
    }

    public float getOutputDpi() {
        return outputDpi;
    }

    public void setOutputDpi(float outputDpi) {
        this.outputDpi = outputDpi;
    }

    public boolean isIncludeImages() {
        return includeImages;
    }

    public void setIncludeImages(boolean includeImages) {
        this.includeImages = includeImages;
    }
}
