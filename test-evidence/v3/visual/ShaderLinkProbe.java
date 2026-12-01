package fala.qa;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yesman.epicfight.client.renderer.shader.compute.loader.ComputeShaderProvider;

@Mixin(value=ComputeShaderProvider.class, remap=false)
abstract class ShaderLinkProbe {
    @Inject(method="reloadComputeShaders", at=@At("RETURN"), require=1, remap=false)
    private static void verifyLinked(CallbackInfo callback) {
        var program = ComputeShaderProvider.meshComputeVanilla;
        boolean linked = program != null && program.isLinked();
        System.out.println("[Fala visual QA] vanilla skin compute program GL_LINK_STATUS=" + linked);
    }
}
