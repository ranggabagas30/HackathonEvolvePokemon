import UIKit
import core
import evolve_shared

@main
class AppDelegate: UIResponder, UIApplicationDelegate {
    
    func application(_ application: UIApplication, didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]?) -> Bool {
        let host = Bundle.main.infoDictionary!["HOST"] as! String
        let deviceId = UIDevice.current.identifierForVendor?.uuidString ?? "ios-${random()}"
        print(host)
        print(deviceId)
        print(AppInfo.appVersion)
        KoinKt.doInitKoin(
            context: NSObject(),
            host: host,
            deviceId: deviceId,
            version: AppInfo.appVersion
        )
        return true
    }

    // MARK: UISceneSession Lifecycle
    func application(_ application: UIApplication, configurationForConnecting connectingSceneSession: UISceneSession, options: UIScene.ConnectionOptions) -> UISceneConfiguration {
        return UISceneConfiguration(name: "Default Configuration", sessionRole: connectingSceneSession.role)
    }
}
