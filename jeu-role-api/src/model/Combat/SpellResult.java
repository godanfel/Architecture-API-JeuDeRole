package model.Combat;

import java.util.List;

/**
 * Résultat d'un sort : dégâts infligés, PV soignés et participants touchés.
 * Les champs qui ne concernent pas le sort valent 0.
 */
public record SpellResult(Spell spell, int damage, int healed, List<String> targets) {
}
