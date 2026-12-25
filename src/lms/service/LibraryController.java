package lms.service;

import lms.exception.ItemNotAvailableException;
import lms.model.Book;
import lms.model.DVD;
import lms.model.LibraryItem;
import lms.model.Member;

import java.util.ArrayList;
import java.util.List;

public class LibraryController {

    private final Library library;
    private final List<LibraryItem> items = new ArrayList<>();

    public LibraryController(Library library){
        this.library = library;
    }

    public void addItem(String type, String id, String title, String detail){
        for(LibraryItem item : items){
            if(item.getId() == id){
                throw new IllegalArgumentException("ID cannot be duplicated");
            }
        }
        switch(type){
            case "Book" : library.addItem(new Book(id, title, detail));
            case "DVD" : library.addItem(new DVD(id, title, checkDetailValidation(detail, "Duration")));
            case "Magazine" : library.addItem(new DVD(id, title, checkDetailValidation(detail, "Issue Number")));
            default : throw new IllegalArgumentException("Item type is invalid -> " + type);
        }
    }

    public int checkDetailValidation(String detail, String name){
        try{
            return Integer.parseInt(detail.trim());
        }catch (NumberFormatException e){
            throw new IllegalArgumentException(name + " must be a whole number");
        }
    }

    public void borrow(String itemId, String memberId) throws ItemNotAvailableException {
        library.borrowItem(itemId, memberId);
    }

    public void giveBack(String itemId) throws ItemNotAvailableException{
        library.returnItem(itemId);
    }

    public List<LibraryItem> getitems(){
        return library.getItems();
    }

    public List<Member> getiMembers(){
        return library.getMembers();
    }

}
