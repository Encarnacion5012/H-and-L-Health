package com.authservice.aplication.port.in;

import com.authservice.aplication.dto.commands.PageQueryCommand;
import com.authservice.aplication.dto.results.PageResult;
import com.authservice.aplication.dto.results.UserResult;

public interface FindAllUsersUseCase {
    PageResult<UserResult> findAllUsers(PageQueryCommand pageQueryCommand);
}
