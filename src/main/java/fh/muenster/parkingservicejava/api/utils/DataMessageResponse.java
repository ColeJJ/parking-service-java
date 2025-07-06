package fh.muenster.parkingservicejava.api.utils;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({"status", "code", "message"})
public class DataMessageResponse {

    @JsonProperty("status")
    private final String status;
    @JsonProperty("code")
    private final int code;
    @JsonProperty("message")
    private final String data;

    public DataMessageResponse(final int code, final String data) {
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

    public String getData() {
        return data;
    }
}
