package id.ac.unsil.pbo.smartigd.viewmodel;

import id.ac.unsil.pbo.smartigd.model.user.User;
import id.ac.unsil.pbo.smartigd.repository.AuthRepository;
import id.ac.unsil.pbo.smartigd.repository.IgdDataRepository;
import id.ac.unsil.pbo.smartigd.repository.firebase.FirebaseAuthRepository;
import id.ac.unsil.pbo.smartigd.repository.firebase.FirestoreIgdDataRepository;
import id.ac.unsil.pbo.smartigd.service.DashboardAnalyticsService;
import id.ac.unsil.pbo.smartigd.service.EmergencyQueueManager;
import id.ac.unsil.pbo.smartigd.service.EmergencySimulationService;
import id.ac.unsil.pbo.smartigd.service.ResourceAllocationService;
import id.ac.unsil.pbo.smartigd.service.TimeProvider;
import id.ac.unsil.pbo.smartigd.service.TriageScoringEngine;
import id.ac.unsil.pbo.smartigd.service.WaitingTimeEstimator;

/**
 * Dependency Container (Service Locator) untuk aplikasi Android SmartIGD.
 * 100% terhubung langsung ke Firebase Auth & Cloud Firestore (`pbo-project-5c905`) tanpa mode demo lokal.
 */
public final class ServiceLocator {
    private static volatile ServiceLocator instance;

    private final TimeProvider timeProvider;
    private final AuthRepository authRepository;
    private final FirestoreIgdDataRepository firestoreRepository;
    private final TriageScoringEngine triageScoringEngine;
    private final EmergencyQueueManager queueManager;
    private final WaitingTimeEstimator waitingTimeEstimator;
    private final ResourceAllocationService allocationService;
    private final DashboardAnalyticsService analyticsService;
    private final EmergencySimulationService simulationService;
    private User currentUser;

    private ServiceLocator() {
        this.timeProvider = TimeProvider.systemClock();
        this.authRepository = new FirebaseAuthRepository();
        this.firestoreRepository = new FirestoreIgdDataRepository();
        this.triageScoringEngine = new TriageScoringEngine();
        this.queueManager = new EmergencyQueueManager(timeProvider);
        this.waitingTimeEstimator = new WaitingTimeEstimator(queueManager, firestoreRepository);
        this.allocationService = new ResourceAllocationService(queueManager, firestoreRepository, waitingTimeEstimator, timeProvider);
        this.analyticsService = new DashboardAnalyticsService(firestoreRepository, timeProvider);
        this.simulationService = new EmergencySimulationService(
                queueManager, allocationService, triageScoringEngine, analyticsService, firestoreRepository, timeProvider
        );
    }

    public static ServiceLocator getInstance() {
        if (instance == null) {
            synchronized (ServiceLocator.class) {
                if (instance == null) {
                    instance = new ServiceLocator();
                }
            }
        }
        return instance;
    }

    public void startLiveSync(Runnable onUiRefresh) {
        firestoreRepository.startRealtimeSync(() -> {
            queueManager.syncFromSnapshot(firestoreRepository.getTiketRepo().findAll());
            if (onUiRefresh != null) {
                onUiRefresh.run();
            }
        });
    }

    public void addLiveUiListener(Runnable listener) {
        firestoreRepository.addChangeListener(() -> {
            queueManager.syncFromSnapshot(firestoreRepository.getTiketRepo().findAll());
            if (listener != null) {
                listener.run();
            }
        });
    }

    public void stopLiveSync() {
        firestoreRepository.stopRealtimeSync();
    }

    public AuthRepository getAuthRepository() {
        return authRepository;
    }

    public IgdDataRepository getDataRepository() {
        return firestoreRepository;
    }

    public FirestoreIgdDataRepository getFirestoreRepository() {
        return firestoreRepository;
    }

    public TriageScoringEngine getTriageScoringEngine() {
        return triageScoringEngine;
    }

    public EmergencyQueueManager getQueueManager() {
        return queueManager;
    }

    public WaitingTimeEstimator getWaitingTimeEstimator() {
        return waitingTimeEstimator;
    }

    public ResourceAllocationService getAllocationService() {
        return allocationService;
    }

    public DashboardAnalyticsService getAnalyticsService() {
        return analyticsService;
    }

    public EmergencySimulationService getSimulationService() {
        return simulationService;
    }

    public TimeProvider getTimeProvider() {
        return timeProvider;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }
}
