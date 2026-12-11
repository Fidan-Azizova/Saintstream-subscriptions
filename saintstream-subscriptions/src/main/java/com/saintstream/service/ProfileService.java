package com.saintstream.service;

import com.saintstream.dto.ProfileData;
import com.saintstream.exception.ApiException;
import com.saintstream.repository.ProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class ProfileService {

    private final ProfileRepository profileRepository;

    public ProfileService(ProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    public ProfileData getProfile(int userId) {
        return profileRepository.findProfile(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
    }
}
