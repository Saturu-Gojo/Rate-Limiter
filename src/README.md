Conducted concurrency stress testing using ExecutorService, CountDownLatch and AtomicInteger, processing 100,000 requests across 100 iterations per configuration. Identified an 84% test failure rate without synchronization and reduced the observed failure rate to 0% using per-client object-level locking.

# test Results : 
##Without synchronization

Total Tests: 100
Passed: 16
Failed: 84
Failure Rate: 84%

##With synchronization

Total Tests: 100
Passed: 100
Failed: 0
Failure Rate: 0%