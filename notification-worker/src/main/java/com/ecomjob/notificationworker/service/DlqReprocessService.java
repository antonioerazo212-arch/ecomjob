package com.ecomjob.notificationworker.service;

public interface DlqReprocessService {

    DlqReprocessResult reprocess(int batchSize, Long pollTimeoutMs);
}
