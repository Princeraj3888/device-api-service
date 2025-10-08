package com.teletrac;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.teletrac.entity.dto.DevicePayload;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class DeviceApiServiceApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	private final ObjectMapper mapper = new ObjectMapper();

	private DevicePayload samplePayload() {
		DevicePayload p = new DevicePayload();
		p.setRecordType("xxx");
		p.setDeviceId("357370040159770");
		p.setEventDateTime("2014-05-12T05:09:48Z");
		p.setFieldA(68);
		p.setFieldB("xxx");
		p.setFieldC(123.45);
		return p;
	}

	@Test
	void testEchoEndpoint() throws Exception {
		mockMvc.perform(post("/echo")
						.header("Authorization", "Bearer teletracsecrettoken123")
						.contentType(MediaType.APPLICATION_JSON)
						.content(mapper.writeValueAsString(samplePayload())))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.deviceId").value("357370040159770"))
				.andExpect(jsonPath("$.recordType").value("xxx"));
	}

	@Test
	void testDeviceEndpoint() throws Exception {
		mockMvc.perform(post("/device")
						.header("Authorization", "Bearer teletracsecrettoken123")
						.contentType(MediaType.APPLICATION_JSON)
						.content(mapper.writeValueAsString(samplePayload())))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.deviceId").value("357370040159770"));
	}

	@Test
	void testNoContentEndpoint() throws Exception {
		mockMvc.perform(post("/nocontent")
						.header("Authorization", "Bearer teletracsecrettoken123")
						.contentType(MediaType.APPLICATION_JSON)
						.content(mapper.writeValueAsString(samplePayload())))
				.andExpect(status().isNoContent());
	}

	@Test
	void testUnsupportedEndpointReturns400() throws Exception {
		mockMvc.perform(post("/unknown")
						.header("Authorization", "Bearer teletracsecrettoken123")
						.contentType(MediaType.APPLICATION_JSON)
						.content(mapper.writeValueAsString(samplePayload())))
				.andExpect(status().isBadRequest());
	}

	@Test
	void testMissingTokenUnauthorised() throws Exception {
		mockMvc.perform(post("/echo")
						.contentType(MediaType.APPLICATION_JSON)
						.content(mapper.writeValueAsString(samplePayload())))
				.andExpect(status().isUnauthorized());
	}
}
