part smallEngine : FourCylinderEngine;
part bigEngine : SixCylinderEngine;
part def Vehicle {
    variation part engine : Engine {
        variant smallEngine;
        variant bigEngine;
    }
}