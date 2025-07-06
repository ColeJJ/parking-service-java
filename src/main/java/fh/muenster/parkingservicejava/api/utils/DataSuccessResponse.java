package fh.muenster.parkingservicejava.api.utils;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({"status", "code", "data"})
public class DataSuccessResponse<T> {

    @JsonProperty("status")
    private final String status;
    @JsonProperty("code")
    private final int code;
    @JsonProperty("data")
    private final T data;

    public DataSuccessResponse(final int code, final T data) {
        this.status = "success";
        this.code = code;
        this.data = data;
    }

    public String getStatus() {
        return status;
    }

    public int getCode() {
        return code;
    }

    public T getData() {
        return data;
    }
}
