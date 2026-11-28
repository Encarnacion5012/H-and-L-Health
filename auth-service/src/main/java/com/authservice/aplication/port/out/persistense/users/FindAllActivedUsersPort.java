package com.authservice.aplication.port.out.persistense.users;

import com.authservice.aplication.dto.commands.PageQueryCommand;
import com.authservice.aplication.dto.results.PageResult;
import com.authservice.aplication.dto.results.UserResult;


public interface FindAllActivedUsersPort {
    PageResult<UserResult> findAllActivedUsers(PageQueryCommand pageQueryCommand);
}
