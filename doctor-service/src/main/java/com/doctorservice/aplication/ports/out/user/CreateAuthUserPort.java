package com.doctorservice.aplication.ports.out.user;

import java.util.List;

public interface CreateAuthUserPort {
String createAuthUser(String username, String email, String password, List<Integer> roleIds, String profilePhoto);
}
