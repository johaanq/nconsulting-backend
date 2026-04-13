package com.nconsulting.nconsultingbackend.iam.domain.services;

import com.nconsulting.nconsultingbackend.iam.domain.model.AuthenticationResult;
import com.nconsulting.nconsultingbackend.iam.domain.model.commands.SignInCommand;
import com.nconsulting.nconsultingbackend.iam.domain.model.commands.SignUpCommand;

public interface AuthenticationCommandService {

    AuthenticationResult signIn(SignInCommand command);

    AuthenticationResult register(SignUpCommand command);
}
