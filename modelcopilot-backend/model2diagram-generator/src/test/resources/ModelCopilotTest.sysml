package test{
    action def TakePicture {
        item def Image;
        action focus {
            out image : Image;
        }
        action shoot {
            in image : Image;
        }
        succession flow focus.image to shoot.image;
    }

}