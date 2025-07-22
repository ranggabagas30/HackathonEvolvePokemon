Pod::Spec.new do |spec|
    spec.name                  = 'Evolve'
    spec.version               = '1.0.0'
    spec.homepage              = 'https://gitlab.com/kotlin-multiplatform-mobile/evolve'
    spec.source                = { :git => 'https://gitlab.com/kotlin-multiplatform-mobile/evolve.git', :tag => spec.version.to_s }
    spec.license               = { :type => 'MIT', :file => 'LICENSE' }
    spec.summary               = 'Provide browse and evolve pokemon'
    spec.authors      		   =  { 'tossaro' => 'hamzah.tossaro@gmail.com' }
    spec.source_files 		   = "evolve_ios/evolve/Classes/**/*.{swift}"
    spec.resources             = "evolve_ios/evolve/Resources/**/*.{gif,mp3,png,jpeg,jpg,storyboard,xib,xcassets}"
    spec.libraries             = 'c++'
    spec.ios.deployment_target = '14.1'
    spec.static_framework      = true
    spec.dependency 'EvolveShared'
    spec.dependency 'core_shared'
    spec.dependency 'core'
    spec.dependency 'SwiftySound'
    spec.dependency 'Toaster'
    spec.dependency 'SDWebImage'
end
