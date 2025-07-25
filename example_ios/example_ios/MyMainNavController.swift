import UIKit
import core
import core_shared
import evolve_shared
import Evolve

class MyMainNavController: UIViewController {
    @IBOutlet weak var newGameButton: UIButton!
    @IBOutlet weak var continueButton: UIButton!
    
    @IBAction func newGameAction(_ sender: Any) {
        Preferences.value(forKey: EvolveConstant.shared.ONBOARDING_KEY, value: false)
        Preferences.value(forKey: EvolveConstant.shared.EVOLVING_KEY, value: "")
        EvolveKoinKt.deleteRealm()
        performSegue(withIdentifier: "MyMainToMainNav", sender: nil)
    }
    
    @IBAction func continueAction(_ sender: Any) {
        performSegue(withIdentifier: "MainToDetailNav", sender: nil)
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        continueButton.tintColor = .primary
        newGameButton.tintColor = .primary
        newGameButton.layer.cornerRadius = newGameButton.bounds.height / 2
        if #available(iOS 15.0, *) {
            var config = UIButton.Configuration.filled()
            config.cornerStyle = .capsule
            newGameButton.configuration = config
            continueButton.configuration = config
        } else {
            // TODO: set new game button style
        }
        let isEvolving = Preferences.value(forKey: EvolveConstant.shared.EVOLVING_KEY, defaultValue: "")
        if isEvolving.isEmpty {
            continueButton.isHidden = true
        }
    }
}
