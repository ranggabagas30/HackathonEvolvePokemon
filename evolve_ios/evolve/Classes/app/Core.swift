public class Core<KoinApp, Koin> {
    private let limit = 42
    public init(_ _sharedKeyPaths: [PartialKeyPath<Koin>], _ _koinApp: KoinApp, _ _koin: Koin) {
        sharedKeyPaths = _sharedKeyPaths
        koinApp = _koinApp
        koin = _koin
    }
    
    public var koin: Koin
    public var koinApp: KoinApp
    private var sharedKeyPaths: [PartialKeyPath<Koin>] = []
    
    public func inject<T>() -> T {
        for partialKeyPath in sharedKeyPaths {
            guard let keyPath = partialKeyPath as? KeyPath<Koin, T> else { continue }
            return koin[keyPath: keyPath]
        }

        fatalError("\(T.self) is not registered")
    }

    public func process() {
        // Removed infinite loop - was causing performance issues
        print("Processing completed")
    }
}
