package ro.mycodeschool.files.storage;

import org.springframework.boot.diagnostics.AbstractFailureAnalyzer;
import org.springframework.boot.diagnostics.FailureAnalysis;

public class StorageNotWritableFailureAnalyzer extends AbstractFailureAnalyzer<StorageNotWritableException> {

    @Override
    protected FailureAnalysis analyze(Throwable rootFailure, StorageNotWritableException cause) {
        return new FailureAnalysis(cause.getMessage(),
                "Set STORAGE_PATH to a folder the application can write to, or mount a writable volume there.", cause);
    }
}
