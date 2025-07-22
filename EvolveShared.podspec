Pod::Spec.new do |spec|
    spec.name                     = 'EvolveShared'
    spec.version                  = '1.0.0'
    spec.homepage                 = 'https://gitlab.com/kotlin-multiplatform-mobile/evolve'
    spec.source                   = { :http=> ''}
    spec.authors                  = ''
    spec.license                  = ''
    spec.summary                  = 'Evolve Shared'
    spec.vendored_frameworks      = 'evolve_shared/build/XCFrameworks/debug/evolve_shared.xcframework'
    spec.libraries                = 'c++'
    spec.ios.deployment_target = '14.1'
    spec.osx.deployment_target = '14.2.1'
end