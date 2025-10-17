package com.rojasgroup.controller;

import com.rojasgroup.service.StarWarsService;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RestClient;

@Path("starwars")
public class StarWarsResource{

    @RestClient
    StarWarsService starWarsService;
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public String getMovies() {
        return starWarsService.getMovies();
    }
}
