package controlereconecta;

import com.mrcrayfish.controllable.client.binding.BindingContext;
import com.mrcrayfish.controllable.client.binding.ButtonBinding;
import com.mrcrayfish.controllable.client.input.Buttons;

/** O botão que aparece nas configurações do Controllable; quem guarda a troca é o próprio Controllable. */
final class BotaoDuplicar extends ButtonBinding {
    BotaoDuplicar() {
        super(Buttons.RIGHT_THUMB_STICK, "controlereconecta.key.duplicar_item", "key.categories.inventory", BindingContext.IN_SCREEN);
    }

    /** Falso se o botão foi desligado ou se outra ação das telas usa o mesmo. */
    boolean disponivel() {
        return getButton() >= 0 && !isConflictingContext();
    }
}
