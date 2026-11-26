package ro.mycodeschool.notes.config;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "paging")
@Validated
public record PagingProperties(@Min(1) @Max(200) int defaultPageSize, @Min(1) @Max(200) int maxPageSize) {

    @JsonIgnore
    @AssertTrue(message = "paging.default-page-size must not be greater than paging.max-page-size")
    public boolean isDefaultPageSizeWithinMax() {
        return defaultPageSize <= maxPageSize;
    }
}
