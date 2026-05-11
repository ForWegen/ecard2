package com.dlm.points.controller;

import com.dlm.points.entity.DriverPointsAccount;
import com.dlm.points.service.IDriverPointsAccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DriverPointsAccountController.class)
public class DriverPointsAccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IDriverPointsAccountService driverPointsAccountService;

    @Test
    public void testGetById_Success() throws Exception {
        DriverPointsAccount account = new DriverPointsAccount();
        account.setId(1L);
        account.setDriverId(1001L);
        account.setTotalPoints(5000);
        
        when(driverPointsAccountService.getById(1L)).thenReturn(account);

        mockMvc.perform(get("/driver-points-account/1")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.driverId").value(1001))
                .andExpect(jsonPath("$.totalPoints").value(5000));
    }

    @Test
    public void testGetById_NotFound() throws Exception {
        when(driverPointsAccountService.getById(999L)).thenReturn(null);

        mockMvc.perform(get("/driver-points-account/999")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}
