
/*
 *
 *  * Copyright (c) Crio.Do 2019. All rights reserved
 *
 */

package com.crio.qeats.services;

import com.crio.qeats.QEatsApplication;
import com.crio.qeats.dto.Restaurant;
import com.crio.qeats.exchanges.GetRestaurantsRequest;
import com.crio.qeats.exchanges.GetRestaurantsResponse;
import com.crio.qeats.repositoryservices.RestaurantRepositoryService;
import com.crio.qeats.utils.GeoLocation;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import lombok.extern.log4j.Log4j2;
import net.bytebuddy.asm.Advice.Local;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Log4j2
public class RestaurantServiceImpl implements RestaurantService {

  private final Double peakHoursServingRadiusInKms = 3.0;
  private final Double normalHoursServingRadiusInKms = 5.0;
  @Autowired
  private RestaurantRepositoryService restaurantRepositoryService;


  // TODO: CRIO_TASK_MODULE_RESTAURANTSAPI - Implement findAllRestaurantsCloseby.
  // Check RestaurantService.java file for the interface contract.
  /**
   * Get all the restaurants that are open now within a specific service radius.
   * - For peak hours: 8AM - 10AM, 1PM-2PM, 7PM-9PM
   * - service radius is 3KMs.
   * - All other times, serving radius is 5KMs.
   * - If there are no restaurants, return empty list of restaurants.
   * @param getRestaurantsRequest valid lat/long
   * @param currentTime current time.
   * @return GetRestaurantsResponse object containing a list of open restaurants or an
   *     empty list if none fits the criteria.
   */

  @Override
  public GetRestaurantsResponse findAllRestaurantsCloseBy(
      GetRestaurantsRequest getRestaurantsRequest, LocalTime currentTime) {
        List<Restaurant> tempOutput = new ArrayList<>();
        GeoLocation gl = new GeoLocation(getRestaurantsRequest.getLatitude(), getRestaurantsRequest.getLongitude());
        if(currentTime.isAfter(LocalTime.of(7, 59))&&currentTime.isBefore(LocalTime.of(10, 1)) ||
         currentTime.isAfter(LocalTime.of(12, 59))&&currentTime.isBefore(LocalTime.of(14, 1))||
         currentTime.isAfter(LocalTime.of(18, 59))&&currentTime.isBefore(LocalTime.of(21, 1))){
          tempOutput = restaurantRepositoryService.findAllRestaurantsCloseBy(gl.getLatitude(), gl.getLongitude(), currentTime, peakHoursServingRadiusInKms);
        }
        else{
          tempOutput = restaurantRepositoryService.findAllRestaurantsCloseBy(gl.getLatitude(), gl.getLongitude(), currentTime, normalHoursServingRadiusInKms);
        }
        GetRestaurantsResponse output = new GetRestaurantsResponse(tempOutput);
     return output;
  }


}

