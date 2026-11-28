package com.authservice.aplication.port.out.persistense.users;

import com.authservice.aplication.dto.commands.PageQueryCommand;
import com.authservice.aplication.dto.results.PageResult;
import com.authservice.aplication.dto.results.UserResult;

public interface FindAllUsersPort {
    PageResult<UserResult> findAllUsers(PageQueryCommand pageQueryCommand);
}
