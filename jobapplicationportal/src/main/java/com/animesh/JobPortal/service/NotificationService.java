package com.animesh.JobPortal.service;

import com.animesh.JobPortal.dto.MailBody;

public interface NotificationService {

    void sendSimpleMail(MailBody mailBody);
}
