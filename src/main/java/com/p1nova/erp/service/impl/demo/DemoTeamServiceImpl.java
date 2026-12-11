package com.p1nova.erp.service.impl.demo;

import com.p1nova.erp.dto.demo.DemoTeamDTO;
import com.p1nova.erp.exception.ResourceNotFoundException;
import com.p1nova.erp.service.demo.DemoTeamService;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DemoTeamServiceImpl implements DemoTeamService {

    private final List<DemoTeamDTO> teams = List.of(

            new DemoTeamDTO(
                    1L, "Backend Development Team",
                    1001L, "Rahul Sharma",
                    "Engineering", 5,
                    List.of(
                            "Rahul Sharma",
                            "Arjun Kumar",
                            "Priya Reddy",
                            "Kiran Rao",
                            "Sneha Patel"
                    ),
                    "ACTIVE"
            ),

            new DemoTeamDTO(
                    2L, "Frontend Development Team",
                    1006L, "Ananya Verma",
                    "Engineering", 4,
                    List.of(
                            "Ananya Verma",
                            "Vikram Singh",
                            "Meera Nair",
                            "Rohit Das"
                    ),
                    "ACTIVE"
            ),

            new DemoTeamDTO(
                    3L, "Human Resources Team",
                    1010L, "Divya Sharma",
                    "Human Resources", 3,
                    List.of(
                            "Divya Sharma",
                            "Neha Kapoor",
                            "Amit Verma"
                    ),
                    "ACTIVE"
            ),

            new DemoTeamDTO(
                    4L, "Finance Team",
                    1013L, "Suresh Reddy",
                    "Finance", 3,
                    List.of(
                            "Suresh Reddy",
                            "Pooja Mehta",
                            "Naveen Kumar"
                    ),
                    "ACTIVE"
            ),

            new DemoTeamDTO(
                    5L, "Sales Team",
                    1016L, "Karthik Rao",
                    "Sales", 4,
                    List.of(
                            "Karthik Rao",
                            "Manoj Kumar",
                            "Swathi Reddy",
                            "Anil Sharma"
                    ),
                    "INACTIVE"
            )
    );

    @Override
    public List<DemoTeamDTO> getAllTeams() {
        return teams;
    }

    @Override
    public DemoTeamDTO getTeamById(Long teamId) {

        return teams.stream()
                .filter(team -> team.id().equals(teamId))
                .findFirst()
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Demo team not found with ID: " + teamId
                        )
                );
    }
}