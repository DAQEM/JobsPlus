package com.daqem.jobsplus.client.gui.jobs.components.conditions;

import com.daqem.arc.api.condition.ConditionDescription;
import com.daqem.arc.api.condition.ICondition;
import com.daqem.uilib.gui.component.text.multiline.MultiLineTextComponent;

public class DefaultConditionComponent extends AbstractConditionComponent {

    /** Uses Arc's shared presentation, including descriptions registered by other mods. */
    public DefaultConditionComponent(ICondition condition) {
        ConditionDescription description = condition.describe();
        MultiLineTextComponent nameComponent = new MultiLineTextComponent(10, 0, getWidth() - 10, description.name(), 0xFF1E1410);
        MultiLineTextComponent descriptionComponent = new MultiLineTextComponent(10, nameComponent.getHeight(), getWidth() - 10, description.text(), 0xFFD8BF96);

        this.addComponent(nameComponent);
        this.addComponent(descriptionComponent);

        this.setHeight(nameComponent.getHeight() + descriptionComponent.getHeight());
    }
}
